import { CommonModule } from '@angular/common';
import { Component, computed, input } from '@angular/core';

interface PaletaCapa {
  fundo: string;
  destaque: string;
  texto: string;
}

const PALETAS_EDITORIAIS: readonly PaletaCapa[] = [
  { fundo: '#153b61', destaque: '#8fc6f0', texto: '#d1e5f7' },
  { fundo: '#255a52', destaque: '#94d6ad', texto: '#daf0d7' },
  { fundo: '#842f40', destaque: '#f4b9a2', texto: '#ffe4dc' },
  { fundo: '#252d60', destaque: '#aab6fa', texto: '#e4e6ff' },
  { fundo: '#214d69', destaque: '#98d2f0', texto: '#e3f3fc' },
  { fundo: '#50365e', destaque: '#d6b2ea', texto: '#f3e7fa' },
  { fundo: '#2e5137', destaque: '#a5d6b2', texto: '#e6f5ea' },
  { fundo: '#724723', destaque: '#f3c986', texto: '#fff0cf' }
];

@Component({
  selector: 'app-editorial-cover',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div
      class="cover-shell"
      [class.cover-sm]="tamanho() === 'sm'"
      [class.cover-md]="tamanho() === 'md'"
      [class.cover-lg]="tamanho() === 'lg'"
      [style.background-color]="paleta().fundo"
    >
      <div class="cover-top">
        <span class="cover-kicker" [style.color]="paleta().destaque">
          {{ categoria() || 'ACERVO' | uppercase }}
        </span>
        <h4 class="cover-title" [style.color]="paleta().texto">{{ titulo() }}</h4>
      </div>

      <div class="cover-graphic" aria-hidden="true">
        <svg viewBox="0 0 88 54" fill="none" xmlns="http://www.w3.org/2000/svg">
          <circle cx="44" cy="27" r="22" [attr.stroke]="paleta().destaque" stroke-opacity="0.35" stroke-width="1.2" />
          <circle cx="44" cy="27" r="13" [attr.stroke]="paleta().texto" stroke-opacity="0.55" stroke-width="1.2" />
          <path d="M12 42H76" [attr.stroke]="paleta().destaque" stroke-opacity="0.45" stroke-width="1.2" />
        </svg>
      </div>

      <div class="cover-credits">
        <span class="cover-author" [style.color]="paleta().texto">{{ autor() }}</span>
        <span class="cover-publisher" [style.color]="paleta().destaque">
          {{ editora() || 'EDIÇÕES ACADÊMICAS' | uppercase }}
        </span>
      </div>
    </div>
  `,
  styles: [
    `
      .cover-shell {
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        overflow: hidden;
        border-radius: 4px;
        box-shadow: 0 6px 16px rgba(20, 45, 73, 0.14);
        flex-shrink: 0;
      }

      .cover-sm {
        width: 68px;
        height: 90px;
        padding: 7px 6px 6px 8px;
        border-radius: 3px;
      }

      .cover-md {
        width: 112px;
        height: 146px;
        padding: 10px 9px 9px 12px;
      }

      .cover-lg {
        width: 260px;
        height: 320px;
        padding: 22px 20px 20px 24px;
        border-radius: 8px;
      }

      .cover-top {
        display: flex;
        flex-direction: column;
        gap: 4px;
      }

      .cover-kicker {
        font-size: 7px;
        font-weight: 700;
        letter-spacing: 0.7px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .cover-lg .cover-kicker {
        font-size: 10px;
        letter-spacing: 1.2px;
      }

      .cover-title {
        margin: 0;
        font-size: 10.5px;
        font-weight: 700;
        line-height: 1.25;
        display: -webkit-box;
        -webkit-line-clamp: 3;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .cover-sm .cover-title {
        font-size: 7px;
        -webkit-line-clamp: 2;
      }

      .cover-lg .cover-title {
        font-size: 20px;
        line-height: 1.3;
        -webkit-line-clamp: 4;
      }

      .cover-graphic {
        width: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
      }

      .cover-graphic svg {
        width: 82%;
        height: auto;
      }

      .cover-credits {
        display: flex;
        flex-direction: column;
        gap: 2px;
      }

      .cover-author {
        font-size: 7px;
        font-weight: 600;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .cover-publisher {
        font-size: 5.5px;
        font-weight: 700;
        letter-spacing: 0.45px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .cover-lg .cover-author {
        font-size: 13px;
      }

      .cover-lg .cover-publisher {
        font-size: 10px;
      }
    `
  ]
})
export class EditorialCoverComponent {
  readonly titulo = input.required<string>();
  readonly autor = input.required<string>();
  readonly categoria = input<string>('');
  readonly editora = input<string>('');
  readonly tamanho = input<'sm' | 'md' | 'lg'>('md');

  readonly paleta = computed<PaletaCapa>(() => {
    const chave = `${this.categoria()}|${this.titulo()}`;
    let hash = 0;
    for (let i = 0; i < chave.length; i++) {
      hash = (hash * 31 + chave.charCodeAt(i)) >>> 0;
    }
    return PALETAS_EDITORIAIS[hash % PALETAS_EDITORIAIS.length];
  });
}
